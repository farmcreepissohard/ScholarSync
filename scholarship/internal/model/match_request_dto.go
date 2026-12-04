package model

type MatchRequestDto struct {
	TargetRanks []string `json:"targetRanks"`
	Nationality string   `json:"nationality"`
	CleanText   string   `json:"cleanText"`
	Limit       int      `json:"limit"`
}
