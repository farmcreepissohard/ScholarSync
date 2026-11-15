package repository

import (
	"context"
	"encoding/json"
	"fmt"
	"scholarship/internal/domain"
	"scholarship/internal/model"
	"time"

	"github.com/elastic/go-elasticsearch/v9"
	"github.com/elastic/go-elasticsearch/v9/typedapi/esdsl"
	"github.com/elastic/go-elasticsearch/v9/typedapi/types"
)

type baseRepository struct {
	es *elasticsearch.TypedClient
}

// Search implements [domain.Repository].
func (b *baseRepository) Search(filter model.ScholarshipFilterDto) ([]model.ScholarshipResponseDto, error) {
	prepared := b.es.Search().
		Index("scholarships").
		Pretty(true)

	var condition []types.QueryVariant

	if filter.Id != "" {
		condition = append(condition, esdsl.NewTermQuery("id.keyword", esdsl.NewFieldValue().String(filter.Id)))
		// condition = append(condition, esdsl.NewMatchQuery("id", filter.Id))
	}
	if filter.Name != "" {
		condition = append(condition, esdsl.NewMatchQuery("name", filter.Name))
	}
	if filter.Nation != "" {
		condition = append(condition, esdsl.NewMatchQuery("nation", filter.Nation))
	}
	if filter.Rank != "" {
		condition = append(condition, esdsl.NewMatchQuery("ranks", filter.Rank))
	}
	if filter.University != "" {
		condition = append(condition, esdsl.NewMatchQuery("university", filter.University))
	}
	if !filter.Deadline.IsZero() {
		condition = append(condition, esdsl.NewDateRangeQuery("deadline").Gte(filter.Deadline.Format(time.RFC3339)))
	}

	res, err := prepared.Query(esdsl.NewBoolQuery().Must(condition...)).Do(context.Background())
	if err != nil {
		return nil, err
	}

	fmt.Println("res: ", res)
	fmt.Println("total: ", res.Hits.Total.Value)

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
