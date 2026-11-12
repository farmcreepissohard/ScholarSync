package main

import (
	"context"
	"crawler/internal/publisher"
	"crawler/internal/repository"
	"crawler/internal/service"
	"log"
	"os"
	"time"

	"github.com/gocolly/colly/v2"
	"github.com/jackc/pgx/v5/pgxpool"
	"github.com/joho/godotenv"
	"github.com/rabbitmq/amqp091-go"
)

func retryConnection(ctx context.Context, dbUrl string) *pgxpool.Pool {
	var dbpool *pgxpool.Pool
	var err error

	for i := range 5 {
		dbpool, err = pgxpool.New(ctx, dbUrl)
		if err == nil {
			err = dbpool.Ping(ctx)
			if err == nil {
				return dbpool
			}
		}
		log.Println("[Crawler] Retry connect to database: ", i, " time(s), try on ", 1<<i, " seconds")
		time.Sleep((1 << i) * time.Second)
	}

	if err != nil {
		log.Fatalln("[Crawler] Unable to connect to database: ", err)
	}

	return nil
}

func main() {

	if err := godotenv.Load(); err != nil {
		log.Println("[Crawler] No .env file found, relying on environment variables")
	}

	dbUrl := os.Getenv("DATABASE_URL")
	if dbUrl == "" {
		log.Fatalln("[Crawler] DATABASE_URL is not set")
	}

	ctx := context.Background()

	dbpool := retryConnection(ctx, dbUrl)

	defer dbpool.Close()

	colly := colly.NewCollector(
		colly.AllowedDomains("www.scholars4dev.com"),
		colly.UserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Safari/537.36"),
	)

	conn, err := amqp091.Dial(os.Getenv("RABBITMQ_URL"))
	if err != nil {
		log.Fatal("[Crawler] Message queue dial error: ", err)
	}
	defer conn.Close()

	ch, err := conn.Channel()
	if err != nil {
		log.Fatal("[Crawler] Message queue channel error: ", err)
	}
	defer ch.Close()

	repository := repository.NewRepository(dbpool)
	publisher := publisher.NewScholarshipPublisher(ch)
	service := service.NewService(colly, repository, publisher)

	service.CrawlData()

}
