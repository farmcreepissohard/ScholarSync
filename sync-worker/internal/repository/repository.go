package repository

import (
	"context"
	"log"
	"sync-worker/internal/model"

	"github.com/elastic/go-elasticsearch/v9"
)

type Repository interface {
	InsertScholarshipESIndex(model.Scholarship) error
}

type repository struct {
	es *elasticsearch.TypedClient
}

func NewRepository(es *elasticsearch.TypedClient) Repository {
	return &repository{es: es}
}

func (r *repository) InsertScholarshipESIndex(scholarship model.Scholarship) error {
	if _, err := r.es.Index("scholarships").Id(scholarship.Id).Document(scholarship).Do(context.Background()); err != nil {
		log.Println("[Sync Worker] [Repository] [Error] index document error: ", err)
		return err
	}

	log.Println("[Sync Worker] [Repository] insert scholarship ES Index successfully")

	return nil
}
