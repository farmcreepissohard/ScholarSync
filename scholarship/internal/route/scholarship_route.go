package route

import (
	"scholarship/internal/controller"

	"github.com/gin-gonic/gin"
)

func ScholarshipRoute(r *gin.Engine, controller *controller.Controller) {
	v1 := r.Group("/api/v1")
	{
		v1.GET("/scholarships", controller.QueryScholarship)
	}
}
