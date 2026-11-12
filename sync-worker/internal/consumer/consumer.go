package consumer

import (
	"encoding/json"
	"log"
	"sync-worker/internal/model"
	"sync-worker/internal/service"

	"github.com/rabbitmq/amqp091-go"
)

type Consumer interface {
	ReceiveScholarship()
}

type consumer struct {
	ch      *amqp091.Channel
	service service.Service
}

func NewConsumer(ch *amqp091.Channel, service service.Service) Consumer {
	return &consumer{ch: ch, service: service}
}

func (c *consumer) ReceiveScholarship() {
	q, err := c.ch.QueueDeclare("ES_index", true, false, false, false, nil)
	if err != nil {
		log.Fatal("[Sync Worker] [Consumer] [Error] Message queue declare error: ", err)
	}

	msgs, err := c.ch.Consume(q.Name, "", false, false, false, false, nil)
	if err != nil {
		log.Fatal("[Sync Worker] [Consumer] [Error] Consumer message error: ", err)
	}

	go func() {
		for d := range msgs {
			log.Println("[Sync Worker] [Consumer] Receive message: ", string(d.Body))

			var scholarship model.Scholarship
			if err := json.Unmarshal(d.Body, &scholarship); err != nil {
				log.Println("[Sync Worker] [Consumer] [Error] unmarshall message delivery error: ", err)
				d.Nack(false, false)
				continue
			}

			if err := c.service.HandleScholarshipReceive(scholarship); err != nil {
				log.Println("[Sync Worker] [Consumer] [Error] service handle message error: ", err)
				d.Nack(false, true)
				continue
			}

			d.Ack(false)
			log.Println("[Sync Worker] [Consumer] completed ", scholarship.Id)
		}
	}()

	select {}
}
