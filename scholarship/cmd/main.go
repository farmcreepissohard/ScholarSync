package main

import (
	"context"
	"log"
	"os"
	"scholarship/internal/controller"
	"scholarship/internal/repository"
	"scholarship/internal/route"
	"scholarship/internal/service"

	"github.com/elastic/go-elasticsearch/v9"
	"github.com/redis/go-redis/v9"
)

func main() {
	rdb := redis.NewClient(&redis.Options{
		Addr:     os.Getenv("REDIS_DB_ADDRESS"),
		Password: os.Getenv("REDIS_DB_PASSWORD"),
		DB:       0,
	})
	defer rdb.Close()

	esUrl := os.Getenv("ELASTIC_SEARCH_URL")
	if esUrl == "" {
		log.Fatal("Missing elastic search url")
	}
	es, err := elasticsearch.NewTyped(
		elasticsearch.WithAddresses(esUrl),
	)
	if err != nil {
		log.Fatal(err)
	}
	defer es.Close(context.Background())

	repo := repository.NewBaseRepository(es)
	// cacheRepo := repository.NewCacheRepository(rdb)
	// repo := repository.NewProxyRepository(cacheRepo, baseRepo)
	service := service.NewService(repo)
	controller := controller.NewController(service)

	r := route.SetupRouter(route.RouterDependency{ScholarshipController: controller})
	r.Run(":8081")

}
