package model

type ScholarshipFilterDto struct {
	Id         string `json:"id"`
	Name       string `json:"name"`
	University string `json:"university"`
	Rank       string `json:"rank"`
	Nation     string `json:"nation"`
}
