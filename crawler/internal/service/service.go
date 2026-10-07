package service

import (
	"crawler/internal/models"
	"crawler/internal/repository"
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
			Id:             "sch-001",
			Name:           "Presidential Scholarship",
			University:     "Harvard University",
			Nation:         "United States",
			Rank:           "Top 5",
			Specialization: "Computer Science",
			CoverageType:   "Full",
			Amount:         50000.0,
			IncludesLiving: true,
			MinGPA:         3.8,
			MinIELTS:       7.5,
			RequiredExams:  []string{"GRE", "SAT"},
			Deadline:       time.Now(),
		},
		{
			Id:             "sch-002",
			Name:           "Global Excellence Scholarship",
			University:     "University of Oxford",
			Nation:         "United Kingdom",
			Rank:           "Top 10",
			Specialization: "Data Science",
			CoverageType:   "Partial",
			Amount:         25000.0,
			IncludesLiving: false,
			MinGPA:         3.6,
			MinIELTS:       7.0,
			RequiredExams:  []string{"GMAT"},
			Deadline:       time.Now(),
		},
		{
			Id:             "sch-003",
			Name:           "ASEAN Leadership Scholarship",
			University:     "National University of Singapore (NUS)",
			Nation:         "Singapore",
			Rank:           "Top 20",
			Specialization: "Business Administration",
			CoverageType:   "Full",
			Amount:         35000.0,
			IncludesLiving: true,
			MinGPA:         3.5,
			MinIELTS:       6.5,
			RequiredExams:  []string{},
			Deadline:       time.Now(),
		},
		{
			Id:             "sch-004",
			Name:           "MEXT Research Scholarship",
			University:     "University of Tokyo",
			Nation:         "Japan",
			Rank:           "Top 30",
			Specialization: "Mechanical Engineering",
			CoverageType:   "Full",
			Amount:         18000.0,
			IncludesLiving: true,
			MinGPA:         3.2,
			MinIELTS:       6.0,
			RequiredExams:  []string{"JLPT N2"},
			Deadline:       time.Now(),
		},
		{
			Id:             "sch-005",
			Name:           "DAAD Helmut-Schmidt Programme",
			University:     "LMU Munich",
			Nation:         "Germany",
			Rank:           "Top 50",
			Specialization: "Public Policy",
			CoverageType:   "Full",
			Amount:         15000.0,
			IncludesLiving: true,
			MinGPA:         3.0,
			MinIELTS:       6.5,
			RequiredExams:  []string{},
			Deadline:       time.Now(),
		},
		{
			Id:             "sch-006",
			Name:           "International Postgraduate Scholarship",
			University:     "University of Melbourne",
			Nation:         "Australia",
			Rank:           "Top 40",
			Specialization: "Biomedical Engineering",
			CoverageType:   "Partial",
			Amount:         30000.0,
			IncludesLiving: false,
			MinGPA:         3.4,
			MinIELTS:       7.0,
			RequiredExams:  []string{},
			Deadline:       time.Now(),
		},
		{
			Id:             "sch-007",
			Name:           "KAUST Fellowship",
			University:     "King Abdullah University of Science and Technology",
			Nation:         "Saudi Arabia",
			Rank:           "Top 100",
			Specialization: "Artificial Intelligence",
			CoverageType:   "Full",
			Amount:         40000.0,
			IncludesLiving: true,
			MinGPA:         3.5,
			MinIELTS:       6.5,
			RequiredExams:  []string{"GRE"},
			Deadline:       time.Now(),
		},
	}

	for _, scholarship := range scholarships {
		service.repository.InsertScholarship(scholarship)
	}
}
