package main

import (
	"context"
	"log"
	"net/http"
	"os"

	"github.com/jackc/pgx/v5/pgxpool"
)

func crawlData() {
	res, err := http.Get("")
	if err != nil {
		log.Printf("Disconnected error: %v \n", err)
		return
	}
	defer res.Body.Close()

}

func main() {
	dbUrl := os.Getenv("DATABASE_URL")
	if dbUrl == "" {
		log.Fatal("DATABASE_URL is not set")
	}

	ctx := context.Background()

	dbpool, err := pgxpool.New(ctx, dbUrl)
	if err != nil {
		log.Fatal("Unable to connect to database %v\n", err)
	}
	defer dbpool.Close()

	if err := dbpool.Ping(ctx); err != nil {
		log.Fatalf("Ping failed: %v\n", err)
	}

	// repository := repository.NewRepository(dbpool)

}
