package model

import (
	"encoding/json"
	"time"
)

type Scholarship struct {
	Id         string          `json:"id"`
	Name       string          `json:"name"`
	University string          `json:"university"`
	Ranks      []string        `json:"ranks"`
	Nation     string          `json:"nation"`
	Deadline   time.Time       `json:"deadline"`
	Metadata   json.RawMessage `json:"metadata"`
}
