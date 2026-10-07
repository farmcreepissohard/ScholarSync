package main

import (
	"context"
	"crawler/internal/repository"
	"crawler/internal/service"
	"log"
	"os"

	"github.com/gocolly/colly/v2"
	"github.com/jackc/pgx/v5/pgxpool"
)

func main() {
	dbUrl := os.Getenv("DATABASE_URL")
	if dbUrl == "" {
		// fmt.Println("DATABASE_URL is not set")
		log.Fatal("DATABASE_URL is not set")
	}

	ctx := context.Background()

	dbpool, err := pgxpool.New(ctx, dbUrl)
	if err != nil {
		// fmt.Println("Unable to connect to database: ", err)
		log.Fatal("Unable to connect to database %v\n", err)
	}
	defer dbpool.Close()

	if err := dbpool.Ping(ctx); err != nil {
		// fmt.Println("Ping failed: ", err)
		log.Fatalf("Ping failed: %v\n", err)
	}

	colly := colly.NewCollector(
		colly.AllowedDomains("www.scholars4dev.com"),
		colly.UserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Safari/537.36"),
	)

	repository := repository.NewRepository(dbpool)
	service := service.NewService(colly, repository)

	service.CrawlData()
}
