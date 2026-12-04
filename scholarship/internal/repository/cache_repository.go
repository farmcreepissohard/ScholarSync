package repository

import (
	"scholarship/internal/domain"
	"scholarship/internal/model"

	"github.com/redis/go-redis/v9"
)

type cacheRepository struct {
	redisClient *redis.Client
}

// Match implements [domain.Repository].
func (c *cacheRepository) Match(model.MatchRequestDto) ([]model.ScholarshipResponseDto, error) {
	panic("unimplemented")
}

// Search implements [domain.Repository].
func (c *cacheRepository) Search(model.ScholarshipFilterDto) ([]model.ScholarshipResponseDto, error) {
	panic("unimplemented")
}

func NewCacheRepository(redisClient *redis.Client) domain.Repository {
	return &cacheRepository{redisClient: redisClient}
}
