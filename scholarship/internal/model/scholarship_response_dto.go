package model

import (
	"time"
)

type ScholarshipResponseDto struct {
	Id         string         `json:"id"`
	Name       string         `json:"name"`
	University string         `json:"university"`
	Ranks      []string       `json:"ranks"`
	Nation     string         `json:"nation"`
	Deadline   time.Time      `json:"deadline"`
	Metadata   map[string]any `json:"metadata"`
}
