package repository

import (
	"bytes"
	"context"
	"encoding/json"
	"fmt"
	"scholarship/internal/domain"
	"scholarship/internal/model"
	"strings"
	"time"

	"github.com/elastic/go-elasticsearch/v9"
	"github.com/elastic/go-elasticsearch/v9/typedapi/esdsl"
	"github.com/elastic/go-elasticsearch/v9/typedapi/types"
)

type baseRepository struct {
	es *elasticsearch.TypedClient
}

// Match implements [domain.Repository].
func (b *baseRepository) Match(req model.MatchRequestDto) ([]model.ScholarshipResponseDto, error) {
	if req.Limit <= 0 || req.Limit > 50 {
		req.Limit = 20
	}

	targetGroupQuery := `"international students" "any country"`
	if strings.EqualFold(req.Nationality, "Vietnam") {
		targetGroupQuery += ` Vietnam "Viet Nam" "developing countries" "non-EU" "outside the EU"`
	}

	filters := []map[string]any{
		{
			"bool": map[string]any{
				"should": []map[string]any{
					{"range": map[string]any{"deadline": map[string]any{"gte": "now/d"}}},
					{"term": map[string]any{"deadline": "0001-01-01T00:00:00Z"}},
				},
				"minimum_should_match": 1,
			},
		},
	}

	if len(req.TargetRanks) > 0 {
		filters = append(filters, map[string]any{
			"terms": map[string]any{
				"ranks.keyword": req.TargetRanks,
			},
		})
	}

	should := []map[string]any{
		{
			"match": map[string]any{
				"metadata.target_group": map[string]any{
					"query": targetGroupQuery,
					"boost": 2.0,
				},
			},
		},
	}

	if strings.TrimSpace(req.CleanText) != "" {
		should = append(should, map[string]any{
			"more_like_this": map[string]any{
				"fields":               []string{"name^2", "metadata.description^1.5", "metadata.target_group"},
				"like":                 []string{req.CleanText},
				"min_term_freq":        1,
				"min_doc_freq":         1,
				"max_query_terms":      25,
				"minimum_should_match": "1",
			},
		})
	}

	esQuery := map[string]any{
		"size": req.Limit,
		"query": map[string]any{
			"bool": map[string]any{
				"filter": filters,
				"must_not": []map[string]any{
					{"term": map[string]any{"metadata.description.keyword": ""}},
				},
				"should": should,
			},
		},
	}

	var buf bytes.Buffer
	if err := json.NewEncoder(&buf).Encode(esQuery); err != nil {
		return nil, err
	}

	res, err := b.es.Search().
		Index("scholarships").
		Raw(&buf).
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
