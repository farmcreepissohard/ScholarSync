package router

import "github.com/gin-gonic/gin"

type Router struct {
}

func SetupRouter() *gin.Engine {
	r := gin.Default()

	// v1 := r.Group("/api/v1")
	// {

	// }

	return r
}
