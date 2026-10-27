package publisher

import (
	"context"
	"crawler/internal/model"
	"encoding/json"
	"log"

	"github.com/rabbitmq/amqp091-go"
)

type ScholarshipPublisher interface {
	PublishScholarshipToESIndex(*model.Scholarship)
}

type scholarshipPublisher struct {
	ch *amqp091.Channel
}

func NewScholarshipPublisher(ch *amqp091.Channel) ScholarshipPublisher {
	return &scholarshipPublisher{ch: ch}
}

func (s *scholarshipPublisher) PublishScholarshipToESIndex(m *model.Scholarship) {
	q, err := s.ch.QueueDeclare("ES_index", true, false, false, false, nil)
	if err != nil {
		log.Fatal("[Crawler] [Publisher] [Error] Meessage queue declare error: ", err)
	}

	jsonBytes, err := json.Marshal(m)
	if err != nil {
		log.Fatal("[Crawler] [Publisher] [Error] convert to json error")
	}

	if err := s.ch.PublishWithContext(context.Background(), "", q.Name, false, false, amqp091.Publishing{
		ContentType: "text/plain",
		Body:        jsonBytes,
	}); err != nil {
		log.Fatal("[Crawler] [Publisher] [Error] Publish scholarship error: ", err)
	}

	log.Println("[Crawler] [Publisher] Send message: ", string(jsonBytes))
}
