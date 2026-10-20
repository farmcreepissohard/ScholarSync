package repository

import "sync-worker/internal/model"

type Repository interface {
	InsertScholarshipESIndex(model.Scholarship) error
}

type repository struct{}

func NewRepository() Repository {
	return &repository{}
}

func (r *repository) InsertScholarshipESIndex(scholarship model.Scholarship) error {
	return nil
}
