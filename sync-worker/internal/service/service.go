package service

import (
	"sync-worker/internal/model"
	"sync-worker/internal/repository"
)

type Service interface {
	HandleScholarshipReceive(model.Scholarship) error
}

type service struct {
	repo repository.Repository
}

func NewService(repo repository.Repository) Service {
	return &service{repo: repo}
}

func (s *service) HandleScholarshipReceive(scholarship model.Scholarship) error {
	return s.repo.InsertScholarshipESIndex(scholarship)
}
