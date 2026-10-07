package models

import "time"

type Scholarship struct {
	Id             string    `json:"id"`
	Name           string    `json:"name"`
	University     string    `json:"university"`
	Nation         string    `json:"nation"`
	Rank           string    `json:"rank"`
	Specialization string    `json:"specialization"`
	CoverageType   string    `json:"coverage_type"`
	Amount         float64   `json:"amount"`
	IncludesLiving bool      `json:"include_living"`
	MinGPA         float32   `json:"min_gpa"`
	MinIELTS       float32   `json:"min_ielts"`
	RequiredExams  []string  `json:"required_exams"`
	Deadline       time.Time `json:"deadline"`
}
