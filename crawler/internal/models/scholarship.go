package models

import (
	"encoding/json"
	"time"
)

type Scholarship struct {
	Id         string          `json:"id"`
	Name       string          `json:"name"`
	University string          `json:"university"`
	Rank       string          `json:"rank"`
	Deadline   time.Time       `json:"deadline"`
	Metadata   json.RawMessage `json:"metadata"`
}
