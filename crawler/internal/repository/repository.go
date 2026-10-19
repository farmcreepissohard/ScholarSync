package repository

import (
	"context"
	"crawler/internal/model"
	"encoding/json"
	"log"

	"github.com/jackc/pgx/v5/pgxpool"
)

type Repository interface {
	InsertScholarship(*model.Scholarship) (*model.Scholarship, error)
}

type repository struct {
	dbpool *pgxpool.Pool
}

func NewRepository(dbpool *pgxpool.Pool) Repository {
	return &repository{dbpool: dbpool}
}

func (repository *repository) InsertScholarship(scholarship *model.Scholarship) (*model.Scholarship, error) {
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
		log.Println("[FAILED] [Repository] insert error: ", err)
		json, _ := json.Marshal(scholarship)
		log.Println("[FAILED] [Repository] value failed to json: ", string(json))
		return nil, err
	}

	log.Println("[SUCCESSFUL] [Repository] value id: ", newId)

	scholarship.Id = newId

	return scholarship, nil
}
