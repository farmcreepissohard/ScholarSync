package route

import (
	"scholarship/internal/controller"

	"github.com/gin-gonic/gin"
)

type RouterDependency struct {
	Controller *controller.Controller
}

func SetupRouter(deps RouterDependency) *gin.Engine {
	r := gin.Default()

	ScholarshipRoute(r, deps.Controller)
	InternalRoute(r, deps.Controller)

	return r
}
