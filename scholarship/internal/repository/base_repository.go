package repository

import (
	"context"
	"fmt"
	"scholarship/internal/domain"
	"scholarship/internal/model"

	"github.com/elastic/go-elasticsearch/v9"
	"github.com/elastic/go-elasticsearch/v9/typedapi/esdsl"
)

type baseRepository struct {
	es *elasticsearch.TypedClient
}

// Search implements [domain.Repository].
func (b *baseRepository) Search(scholarship model.ScholarshipFilterDto) error {
	res, err := b.es.Search().
		Index("scholarships").
		Query(esdsl.NewMatchQuery("name", scholarship.Name)).
		Do(context.Background())

	c := res.Hits.Hits

	fmt.Println("wtf ? ", c)

	if err != nil {
		return err
	}

	return nil
}

func NewBaseRepository(es *elasticsearch.TypedClient) domain.Repository {
	return &baseRepository{es: es}
}
