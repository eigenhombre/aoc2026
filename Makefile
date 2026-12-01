SOURCES := $(wildcard src/**/*.clj)

all: test

.PHONY: docker
docker:
	docker build -t aoc2026 .

.PHONY: format
format:
	@command -v cljfmt > /dev/null 2>&1 || \
		(echo "Could not find cljfmt, please install it and ensure it is on your PATH." && exit 1)
	cljfmt fix .

.PHONY: test
test:
	clojure -M:test

.PHONY: clean
clean:
	rm -rf target/ .cpcache/

readme:
	organalia -o README.org src/aoc2026/core.clj
