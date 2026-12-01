;; #+TITLE: Advent of Code 2026

;; Semi-"literate" (as in
;; [[https://en.wikipedia.org/wiki/Literate_programming][Knuth]])
;; solutions to 2026 AOC problems.  I used
;; [[https://github.com/eigenhombre/organalia][organalia]] to generate
;; this README from the source.

;; Not shown here, I defined a ~check~ macro which defines unit-tested
;; assertions I can run with a few keystrokes.

;; organalia: off
(ns aoc2026.core
  (:gen-class)
  (:require [clojure.string :as str]
            [clojure.test :refer [is]]))

(def ^:private checks (atom []))
(defn get-checks [] @checks)
(defn reset-checks! []
  (reset! checks []))

(reset-checks!)

(defn- add-check [f]
  (swap! checks #(conj % f)))

(defmacro check [& exprs]
  `(add-check (fn []
                ~@(for [e exprs]
                    `(assert ~e)))))

;; Give something the tests can call to make sure all expectations are
;; (still) met; return throwaway value on success, throw AssertionError
;; if failure.
(defn run-checks []
  (doseq [f @checks]
    (f))
  :ok)
;; organalia: on

;; * December 1

;; Find the product of the three most common IDs.  This is easily done
;; as a series of purely functional transformations.
(defn product-of-top-3-ids [ids]
  (->> ids
       frequencies
       (sort-by second)
       reverse
       (take 3)
       (map first)
       (apply *)))

(def example-ids
  (list 57 57 55 57 76 78 57 45 43 78 43 76
        43 78 57 45 57 76 43 43 76))

;; On the example data, this gives:
(check
 (= (product-of-top-3-ids example-ids)
    ;;=>
    186276))

;; I saved my input to the desktop as "input":
(comment
  (def input
    (map #(Integer. %)
         (str/split (slurp (str (System/getenv "HOME")
                                "/Desktop/input"))
                    #"\n")))

  ;; For AOC website:
  (product-of-top-3-ids input)
  ;; ... output not shown ...
  )

(defn product-of-bottom-3-ids [ids]
  (->> ids
       frequencies
       (sort-by second)
       ;; reverse   ;; Least common first
       (take 3)
       (map first)
       (apply *)))

(check
  (= (product-of-bottom-3-ids example-ids)
     ;;=>
     193050))

(comment
  ;; For AOC website:
  (product-of-bottom-3-ids input)
  ;; ... output not shown ...
  )

;; You could DRY these two out even more by injecting either ~reverse~
;; or ~identity~ depending on an optional second argument, but
;; probably not worth the trouble.
