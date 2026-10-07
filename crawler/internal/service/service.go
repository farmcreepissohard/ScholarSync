package service

import (
	"crawler/internal/models"
	"crawler/internal/repository"
	"encoding/json"
	"time"

	"github.com/gocolly/colly"
)

type Service interface {
	mockCrawlData()
	crawlData()
}

type service struct {
	colly      *colly.Collector
	repository repository.Repository
}

func NewService(colly *colly.Collector, repository repository.Repository) Service {
	return &service{colly: colly, repository: repository}
}

func (service *service) crawlData() {
	service.colly.OnHTML("afuck", func(e *colly.HTMLElement) {
		e.Request.Visit(e.Attr("fuck"))
	})

	// service.colly.OnRequest(func(r *colly.Request) {
	// 	fmt.Println
	// })
}

func (service *service) mockCrawlData() {
	scholarships := []models.Scholarship{
		{
			Id:         "sch-001",
			Name:       "Presidential Scholarship",
			University: "Harvard University",
			Rank:       "Top 5",
			Deadline:   time.Now(),
			Metadata:   json.RawMessage{},
		},
		{
			Id:         "sch-002",
			Name:       "Global Excellence Scholarship",
			University: "University of Oxford",
			Rank:       "Top 10",
			Deadline:   time.Now(),
			Metadata:   json.RawMessage{},
		},
		{
			Id:         "sch-003",
			Name:       "ASEAN Leadership Scholarship",
			University: "National University of Singapore (NUS)",
			Rank:       "Top 20",
			Deadline:   time.Now(),
			Metadata:   json.RawMessage{},
		},
		{
			Id:         "sch-004",
			Name:       "MEXT Research Scholarship",
			University: "University of Tokyo",
			Rank:       "Top 30",
			Deadline:   time.Now(),
			Metadata:   json.RawMessage{},
		},
		{
			Id:         "sch-005",
			Name:       "DAAD Helmut-Schmidt Programme",
			University: "LMU Munich",
			Rank:       "Top 50",
			Deadline:   time.Now(),
			Metadata:   json.RawMessage{},
		},
		{
			Id:         "sch-006",
			Name:       "International Postgraduate Scholarship",
			University: "University of Melbourne",
			Rank:       "Top 40",
			Deadline:   time.Now(),
			Metadata:   json.RawMessage{},
		},
		{
			Id:         "sch-007",
			Name:       "KAUST Fellowship",
			University: "King Abdullah University of Science and Technology",
			Rank:       "Top 100",
			Deadline:   time.Now(),
			Metadata:   json.RawMessage{},
		},
	}

	for _, scholarship := range scholarships {
		service.repository.InsertScholarship(scholarship)
	}
}
