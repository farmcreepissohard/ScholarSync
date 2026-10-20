package main

import (
	"log"
	"os"
	"sync-worker/internal/consumer"
	"sync-worker/internal/repository"
	"sync-worker/internal/service"

	"github.com/rabbitmq/amqp091-go"
)

func main() {

	repository := repository.NewRepository()

	service := service.NewService(repository)

	conn, err := amqp091.Dial(os.Getenv("RABBITMQ_URL"))
	if err != nil {
		log.Fatal("[Sync Worker] Dial Rabbitmq error: ", err)
	}
	defer conn.Close()

	ch, err := conn.Channel()
	if err != nil {
		log.Fatal("[Sync Worker] Rabbitmq Channel error: ", err)
	}
	defer ch.Close()

	consumer.NewConsumer(ch, service)
}
