package service

import (
	"crawler/internal/model"
	"crawler/internal/repository"
	"encoding/json"
	"fmt"
	"log"
	"regexp"
	"strings"
	"time"

	"github.com/gocolly/colly/v2"
)

type Service interface {
	CrawlData() error
}

type service struct {
	colly      *colly.Collector
	repository repository.Repository
}

func NewService(colly *colly.Collector, repository repository.Repository) Service {
	return &service{colly: colly, repository: repository}
}

func (service *service) CrawlData() error {
	var scholarships []model.Scholarship

	scholarships = append(scholarships, service.scrapFromScholars4Dev()...)

	for _, v := range scholarships {
		// js, err := json.Marshal(v)
		// if err != nil {
		// 	log.Fatal("Error: ", err)
		// }
		// fmt.Println(i, " : ", string(js))

		err := service.repository.InsertScholarship(v)
		if err != nil {
			return err
		}
	}

	return nil
}

func (service *service) scrapFromScholars4Dev() []model.Scholarship {
	c := service.colly

	var scholarships []model.Scholarship

	c.OnHTML("div.post", func(e *colly.HTMLElement) {
		id := e.Attr("id")
		name := e.ChildText("h2 a")
		link := e.ChildAttr("h2 a", "href")

		content := e.ChildText(".entry")

		university := "Invalid"
		reUni := regexp.MustCompile(`(?i)Institution(?:\(s\))?:\s*(.*?)(?:\n|Level)`)
		matchUni := reUni.FindStringSubmatch(content)
		if len(matchUni) > 1 {
			university = strings.TrimSpace(matchUni[1])
		}

		rawDeadline := ""
		reDead := regexp.MustCompile(`(?i)Deadline:\s*(.*?)(?:\n|Course)`)
		matchDead := reDead.FindStringSubmatch(content)
		if len(matchDead) > 1 {
			rawDeadline = strings.TrimSpace(matchDead[1])
		}

		var deadline time.Time
		cleanDateMatch := regexp.MustCompile(`\d{1,2} [a-zA-Z]{3} \d{4}`).FindString(rawDeadline)
		if cleanDateMatch != "" {
			parsedTime, err := time.Parse("02 Jan 2006", cleanDateMatch)
			if err == nil {
				deadline = parsedTime
			}
		}

		rank := "N/A"
		reRank := regexp.MustCompile(`(?i)(?:Level|Degree)(?:s)?(?:\/.*?)?:\s*(.*?)(?:\n|Target)`)
		matchRank := reRank.FindStringSubmatch(content)
		if len(matchRank) > 1 {
			rank = strings.TrimSpace(matchRank[1])
		} else {
			contentLower := strings.ToLower(content)
			var ranks []string
			if strings.Contains(contentLower, "bachelor") || strings.Contains(contentLower, "undergraduate") {
				ranks = append(ranks, "Bachelor")
			}
			if strings.Contains(contentLower, "master") || strings.Contains(contentLower, "postgraduate") {
				ranks = append(ranks, "Master")
			}
			if strings.Contains(contentLower, "phd") || strings.Contains(contentLower, "doctor") || strings.Contains(contentLower, "fellowship") {
				ranks = append(ranks, "PhD")
			}
			if len(ranks) > 0 {
				rank = strings.Join(ranks, ", ")
			}
		}

		metaMap := map[string]interface{}{
			"url":          link,
			"raw_deadline": rawDeadline,
			"scraped_at":   time.Now().Format(time.RFC3339),
		}
		metaBytes, _ := json.Marshal(metaMap)

		item := model.Scholarship{
			Id:         id,
			Name:       name,
			University: university,
			Rank:       rank,
			Deadline:   deadline,
			Metadata:   json.RawMessage(metaBytes),
		}

		scholarships = append(scholarships, item)
	})

	c.OnRequest(func(r *colly.Request) {
		fmt.Println("Crawling from: ", r.URL.String())
	})

	c.OnError(func(_ *colly.Response, err error) {
		log.Println("Error: ", err)
	})

	targetURL := "https://www.scholars4dev.com/"
	c.Visit(targetURL)

	return scholarships
}
