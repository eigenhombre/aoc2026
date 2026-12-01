(ns build
  (:require [clojure.tools.build.api :as b]))

(def lib 'aoc2026/aoc2026)
(def version "0.0.1")
(def class-dir "target/classes")
(def basis (b/create-basis {:project "deps.edn"}))
(def uber-file "target/aoc2026.jar")

(defn clean [_]
  (b/delete {:path "target"}))

