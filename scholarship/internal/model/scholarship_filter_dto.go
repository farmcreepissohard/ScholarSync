package model

import "time"

type ScholarshipFilterDto struct {
	Id         string    `form:"id" json:"id"`
	Name       string    `form:"name" json:"name"`
	University string    `form:"university" json:"university"`
	Rank       string    `form:"rank" json:"rank"`
	Nation     string    `form:"nation" json:"nation"`
	Deadline   time.Time `json:"deadline"`
}
