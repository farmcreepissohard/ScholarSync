package repository

import (
	"context"
	"encoding/json"
	"scholarship/internal/domain"
	"scholarship/internal/model"

	"github.com/elastic/go-elasticsearch/v9"
	"github.com/elastic/go-elasticsearch/v9/typedapi/esdsl"
)

type baseRepository struct {
	es *elasticsearch.TypedClient
}

// Search implements [domain.Repository].
func (b *baseRepository) Search(filter model.ScholarshipFilterDto) ([]model.ScholarshipResponseDto, error) {
	prepared := b.es.Search().
		Index("scholarships").
		Pretty(true)
	if filter.Id != "" {
		prepared.Query(esdsl.NewMatchQuery("id", filter.Id))
	}
	if filter.Name != "" {
		prepared.Query(esdsl.NewMatchQuery("name", filter.Name))
	}
	if filter.Nation != "" {
		prepared.Query(esdsl.NewMatchQuery("nation", filter.Nation))
	}
	if filter.Rank != "" {
		prepared.Query(esdsl.NewMatchQuery("rank", filter.Rank))
	}
	if filter.University != "" {
		prepared.Query(esdsl.NewMatchQuery("university", filter.University))
	}

	res, err := prepared.
		Do(context.Background())
	if err != nil {
		return nil, err
	}

	var scholarships []model.ScholarshipResponseDto

	for _, v := range res.Hits.Hits {
		var scholarship model.ScholarshipResponseDto
		if err := json.Unmarshal(v.Source_, &scholarship); err != nil {
			return nil, err
		}
		scholarships = append(scholarships, scholarship)
	}

	return scholarships, nil
}

func NewBaseRepository(es *elasticsearch.TypedClient) domain.Repository {
	return &baseRepository{es: es}
}
