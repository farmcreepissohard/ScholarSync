package model

import "time"

type ScholarshipResponseDto struct {
	Id         string    `json:"id"`
	Name       string    `json:"name"`
	University string    `json:"university"`
	Ranks      []string  `json:"ranks"`
	Deadline   time.Time `json:"deadline"`
}
