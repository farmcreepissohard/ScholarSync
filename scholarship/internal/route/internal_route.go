package route

import (
	"scholarship/internal/controller"

	"github.com/gin-gonic/gin"
)

func InternalRoute(r *gin.Engine, controller *controller.Controller) {
	v1 := r.Group("internal/api/v1/")
	{
		v1.POST("/scholarships/match", controller.MatchScholarship)
	}
}
