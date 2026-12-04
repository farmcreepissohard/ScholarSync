package repository

import (
	"scholarship/internal/domain"
	"scholarship/internal/model"
)

type proxyRepository struct {
	cache domain.Repository
	base  domain.Repository
}

// Match implements [domain.Repository].
func (p *proxyRepository) Match(model.MatchRequestDto) ([]model.ScholarshipResponseDto, error) {
	panic("unimplemented")
}

// Search implements [domain.Repository].
func (p *proxyRepository) Search(model.ScholarshipFilterDto) ([]model.ScholarshipResponseDto, error) {
	panic("unimplemented")
}

func NewProxyRepository(cache domain.Repository, base domain.Repository) domain.Repository {
	return &proxyRepository{cache: cache, base: base}
}
