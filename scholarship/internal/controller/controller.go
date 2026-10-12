package controller

import (
	"scholarship/internal/domain"
)

type Controller struct {
	service domain.Service
}

func NewController(service domain.Service) *Controller {
	return &Controller{service: service}
}
