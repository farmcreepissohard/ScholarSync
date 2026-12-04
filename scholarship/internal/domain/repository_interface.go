package domain

import "scholarship/internal/model"

type Repository interface {
	Search(model.ScholarshipFilterDto) ([]model.ScholarshipResponseDto, error)
	Match(model.MatchRequestDto) ([]model.ScholarshipResponseDto, error)
}
