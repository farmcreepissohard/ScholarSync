package main

import (
	"context"
	"log"
	"os"
	"sync-worker/internal/consumer"
	"sync-worker/internal/repository"
	"sync-worker/internal/service"

	"github.com/elastic/go-elasticsearch/v9"
	"github.com/joho/godotenv"
	"github.com/rabbitmq/amqp091-go"
)

func main() {

	if err := godotenv.Load(); err != nil {
		log.Println("[Sync Worker] [Error] No .env file found, relying on environment variables")
	}

	es, err := elasticsearch.NewTyped(
		elasticsearch.WithAddresses(os.Getenv("ELASTIC_SEARCH_URL")),
	)
	if err != nil {
		log.Fatal("[Sync Worker] [Error] Elastic Search init error: ", err)
	}
	defer es.Close(context.Background())

	repository := repository.NewRepository(es)

	service := service.NewService(repository)

	conn, err := amqp091.Dial(os.Getenv("RABBITMQ_URL"))
	if err != nil {
		log.Fatal("[Sync Worker] [Error] Dial Rabbitmq error: ", err)
	}
	defer conn.Close()

	ch, err := conn.Channel()
	if err != nil {
		log.Fatal("[Sync Worker] [Error] Rabbitmq Channel error: ", err)
	}
	defer ch.Close()

	consumer := consumer.NewConsumer(ch, service)
	consumer.ReceiveScholarship()
}
