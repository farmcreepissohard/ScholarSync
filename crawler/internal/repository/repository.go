package repository

import (
	"context"
	"crawler/internal/model"
	"encoding/json"
	"log"

	"github.com/jackc/pgx/v5/pgxpool"
)

type Repository interface {
	InsertScholarship(*model.Scholarship) error
}

type repository struct {
	dbpool *pgxpool.Pool
}

func NewRepository(dbpool *pgxpool.Pool) Repository {
	return &repository{dbpool: dbpool}
}

func (repository *repository) InsertScholarship(scholarship *model.Scholarship) error {
	var newId string
	err := repository.dbpool.QueryRow(
		context.Background(),
		`
		INSERT INTO scholarships (name, university, ranks, nation, metadata, deadline)
		VALUES ($1, $2, $3, $4, $5, $6)
		RETURNING id
		`,
		scholarship.Name, scholarship.University, scholarship.Ranks, scholarship.Nation, scholarship.Metadata, scholarship.Deadline,
	).Scan(&newId)
	if err != nil {
		log.Println("[Crawler] [Repository] [Error] insert error: ", err)
		json, _ := json.Marshal(scholarship)
		log.Println("[Crawler] [Repository] [Error] value failed to json: ", string(json))
		return err
	}

	log.Println("[Crawler] [Repository] value id: ", newId)

	scholarship.Id = newId

	return nil
}
