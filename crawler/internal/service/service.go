package service

import (
	"crawler/internal/model"
	"crawler/internal/publisher"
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
	publisher  publisher.ScholarshipPublisher
}

func NewService(colly *colly.Collector, repository repository.Repository, publisher publisher.ScholarshipPublisher) Service {
	return &service{colly: colly, repository: repository, publisher: publisher}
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

		scholarship := v

		err := service.repository.InsertScholarship(&scholarship)
		if err != nil {
			log.Println("[Crawler] [Service] [Error] insert scholarship error: ", err)
			return err
		}
		service.publisher.PublishScholarshipToESIndex(&scholarship)
	}

	return nil
}

func (service *service) scrapFromScholars4Dev() []model.Scholarship {
	c := service.colly

	var scholarships []model.Scholarship

	reUni := regexp.MustCompile(`(?is)Host Institution\(s\):\s*(.*?)(?:\n|Field|Level)`)
	reDead := regexp.MustCompile(`(?i)Deadline:\s*(.*?)(?:\n|Course)`)
	reD := regexp.MustCompile(`\d{1,2} [a-zA-Z]{3} \d{4}`)
	reNation := regexp.MustCompile(`(?i)Study in:\s*([^\n]+)`)
	reDescription := regexp.MustCompile(`(?is)Brief description:\s*(.*?)(?:Host\s*Institution)`)
	reTargetGroup := regexp.MustCompile(`(?is)Target\s*group(?:\(s\))?:\s*(.*?)(?:\n\s*(?:Scholarship\s*value|Scholarship\s*inclusion|Eligibility|$))`)

	dc := c.Clone()

	dc.OnHTML("div.post", func(e *colly.HTMLElement) {
		item := e.Request.Ctx.GetAny("item").(*model.Scholarship)
		metaMap := e.Request.Ctx.GetAny("metaMap").(map[string]interface{})

		content := e.ChildText(".entry")

		university := ""
		matchUni := reUni.FindStringSubmatch(content)
		if len(matchUni) > 1 {
			university = strings.TrimSpace(matchUni[1])
		}

		description := ""
		matchDescription := reDescription.FindStringSubmatch(content)
		if len(matchDescription) > 1 {
			description = strings.TrimSpace(matchDescription[1])
		}

		targetGroup := ""
		matchTargetGroup := reTargetGroup.FindStringSubmatch(content)
		if len(matchTargetGroup) > 1 {
			targetGroup = strings.TrimSpace(matchTargetGroup[1])
		}

		metaMap["description"] = description
		metaMap["target_group"] = targetGroup

		metaBytes, _ := json.Marshal(metaMap)
		item.Metadata = json.RawMessage(metaBytes)
		item.University = university

		scholarships = append(scholarships, *item)
	})

	c.OnHTML("div.post", func(e *colly.HTMLElement) {
		id := e.Attr("id")
		name := e.ChildText("h2 a")
		link := e.ChildAttr("h2 a", "href")

		content := e.ChildText(".entry")

		rawDeadline := ""
		matchDead := reDead.FindStringSubmatch(content)
		if len(matchDead) > 1 {
			rawDeadline = strings.TrimSpace(matchDead[1])
		}
		var deadline time.Time
		cleanDateMatch := reD.FindString(rawDeadline)
		if cleanDateMatch != "" {
			parsedTime, err := time.Parse("02 Jan 2006", cleanDateMatch)
			if err == nil {
				deadline = parsedTime
			}
		}

		ranks := []string{}
		contentLower := strings.ToLower(content)
		if strings.Contains(contentLower, "bachelor") || strings.Contains(contentLower, "undergraduate") {
			ranks = append(ranks, "BACHELOR")
		}
		if strings.Contains(contentLower, "master") || strings.Contains(contentLower, "postgraduate") {
			ranks = append(ranks, "MASTER")
		}
		if strings.Contains(contentLower, "phd") || strings.Contains(contentLower, "doctor") || strings.Contains(contentLower, "fellowship") {
			ranks = append(ranks, "DOCTOR")
		}
		if len(ranks) == 0 {
			ranks = append(ranks, "NON_DEGREE")
		}

		nation := ""
		matchNation := reNation.FindStringSubmatch(content)
		if len(matchNation) > 1 {
			nation = strings.TrimSpace(matchNation[1])
		}

		metaMap := map[string]interface{}{
			"url":          link,
			"raw_deadline": rawDeadline,
			"scraped_at":   time.Now().Format(time.RFC3339),
		}

		item := model.Scholarship{
			Id:       id,
			Name:     name,
			Ranks:    ranks,
			Nation:   nation,
			Deadline: deadline,
		}

		ctx := colly.NewContext()
		ctx.Put("item", &item)
		ctx.Put("metaMap", metaMap)

		dc.Request("GET", link, nil, ctx, nil)
	})

	c.OnRequest(func(r *colly.Request) {
		fmt.Println("Crawling from: ", r.URL.String())
	})

	c.OnError(func(_ *colly.Response, err error) {
		log.Println("[Crawler] [Service] [Error] Error: ", err)
	})

	targetURL := "https://www.scholars4dev.com/"
	c.Visit(targetURL)

	return scholarships
}
