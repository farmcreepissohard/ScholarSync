package service

import (
	"scholarship/internal/domain"
	"scholarship/internal/model"
)

type service struct {
	repo domain.Repository
}

// Search implements [domain.Service].
func (s *service) Search(model.ScholarshipFilterDto) (model.ScholarshipFilterDto, error) {
	panic("unimplemented")
}

func NewService(repository domain.Repository) domain.Service {
	return &service{repository}
}
