(ns aoc2026.core-test
  (:require [clojure.test :refer [deftest testing is]]
            [aoc2026.core :as core]))

(deftest main-test
  (testing "checks run OK"
    (is (core/run-checks))))

