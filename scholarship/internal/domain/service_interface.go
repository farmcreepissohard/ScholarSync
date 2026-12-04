package domain

import "scholarship/internal/model"

type Service interface {
	Search(model.ScholarshipFilterDto) ([]model.ScholarshipResponseDto, error)
	Match(model.MatchRequestDto) ([]model.ScholarshipResponseDto, error)
}
