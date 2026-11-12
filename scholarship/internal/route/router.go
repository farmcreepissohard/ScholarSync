package route

import (
	"scholarship/internal/controller"

	"github.com/gin-gonic/gin"
)

type RouterDependency struct {
	ScholarshipController *controller.Controller
}

func SetupRouter(deps RouterDependency) *gin.Engine {
	r := gin.Default()

	ScholarshipRoute(r, deps.ScholarshipController)

	return r
}
