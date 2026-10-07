FROM golang:1.27.1-alpine3.24

WORKDIR /app

COPY go.mod go.sum ./

RUN go mod download

COPY . ./

RUN go build -v -o . ./

CMD ["app"]