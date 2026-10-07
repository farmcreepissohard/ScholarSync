package repository

import (
	"context"
	"crawler/internal/models"

	"github.com/jackc/pgx/v5/pgxpool"
)

type Repository interface {
	InsertScholarship(scholarship models.Scholarship) error
}

type repository struct {
	dbpool *pgxpool.Pool
}

func NewRepository(dbpool *pgxpool.Pool) Repository {
	return &repository{dbpool: dbpool}
}

func (repository *repository) InsertScholarship(scholarship models.Scholarship) error {
	var newId int
	err := repository.dbpool.QueryRow(
		context.Background(),
		`
		INSERT INTO scholarships (
			name, university, nation, rank, specialization, 
			coverage_type, amount, include_living, 
			min_gpa, min_ielts, required_exams, 
			deadline
		)
		VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, $12)
		`,
		scholarship.Name, scholarship.University, scholarship.Nation, scholarship.Rank, scholarship.Specialization,
		scholarship.CoverageType, scholarship.Amount, scholarship.IncludesLiving,
		scholarship.MinGPA, scholarship.MinIELTS, scholarship.RequiredExams,
		scholarship.Deadline,
	).Scan(&newId)
	if err != nil {
		return err
	}

	return nil
}
