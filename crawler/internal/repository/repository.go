package repository

import (
	"context"
	"crawler/internal/model"
	"fmt"

	"github.com/jackc/pgx/v5/pgxpool"
)

type Repository interface {
	InsertScholarship(scholarship model.Scholarship) error
}

type repository struct {
	dbpool *pgxpool.Pool
}

func NewRepository(dbpool *pgxpool.Pool) Repository {
	return &repository{dbpool: dbpool}
}

func (repository *repository) InsertScholarship(scholarship model.Scholarship) error {
	var newId string
	err := repository.dbpool.QueryRow(
		context.Background(),
		`
		INSERT INTO scholarships (name, university, rank, metadata, deadline)
		VALUES ($1, $2, $3, $4, $5)
		RETURNING id
		`,
		scholarship.Name, scholarship.University, scholarship.Rank, scholarship.Metadata, scholarship.Deadline,
	).Scan(&newId)
	if err != nil {
		fmt.Println("[Repository] insert error: ", err)
		return err
	}

	return nil
}
