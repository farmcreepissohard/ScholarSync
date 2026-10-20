package repository

import (
	"context"
	"encoding/json"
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
	json, err := json.Marshal(scholarship)
	if err != nil {
		log.Println("[Sync Worker] [Repository] parsing scholarship to json error: ", err)
		return err
	}

	if _, err := r.es.Index("scholarships").Id(scholarship.Id).Document(json).Do(context.Background()); err != nil {
		log.Println("[Sync Worker] [Repository] index document error: ", err)
		return err
	}

	log.Println("[Sync Worker] [Repository] insert scholarship ES Index successfully")

	return nil
}
