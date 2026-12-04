package service

import (
	"scholarship/internal/domain"
	"scholarship/internal/model"
)

type service struct {
	repo domain.Repository
}

// Match implements [domain.Service].
func (s *service) Match(dto model.MatchRequestDto) ([]model.ScholarshipResponseDto, error) {
	return s.repo.Match(dto)
}

// Search implements [domain.Service].
func (s *service) Search(dto model.ScholarshipFilterDto) ([]model.ScholarshipResponseDto, error) {
	return s.repo.Search(dto)
}

func NewService(repository domain.Repository) domain.Service {
	return &service{repository}
}
