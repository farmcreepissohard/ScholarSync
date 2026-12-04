package controller

import (
	"net/http"
	"scholarship/internal/domain"
	"scholarship/internal/model"

	"github.com/gin-gonic/gin"
)

type Controller struct {
	service domain.Service
}

func NewController(service domain.Service) *Controller {
	return &Controller{service: service}
}

func (con *Controller) QueryScholarship(c *gin.Context) {
	var req model.ScholarshipFilterDto
	if err := c.ShouldBindQuery(&req); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}

	res, err := con.service.Search(req)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}

	c.JSON(http.StatusOK, gin.H{"scholarships": res})
}

func (con *Controller) MatchScholarship(c *gin.Context) {
	var req model.MatchRequestDto
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}

	res, err := con.service.Match(req)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}

	c.JSON(http.StatusOK, gin.H{"scholarships": res})
}
