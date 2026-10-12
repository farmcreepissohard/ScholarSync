package domain

import "scholarship/internal/model"

type Repository interface {
	Search(model.ScholarshipFilterDto) error
}
