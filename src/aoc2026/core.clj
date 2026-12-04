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
(defn slurp-input []
  (slurp (str (System/getenv "HOME")
              "/Desktop/input")))
(comment
  (def input
    (map #(Integer. %) (str/split (slurp-input) #"\n")))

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

;; * December 2

;; Helper function to turn a symbol or string into a list of keywords:
(defn- sym->kws [s]
  (->> s
       str
       (map (comp keyword str))
       ;; Keep only valid colors (e.g. ditch newlines):
       (filter #{:r :o :y :g :b :v})
       vec))

;; Example:
(sym->kws 'roygbv)
;;=>
[:r :o :y :g :b :v]

;; The terrain is an endless cycle of the colors (caution: infinite):
(def terrain (->> 'roygbv
                  sym->kws
                  cycle))

;; One can travel as far as one likes:
(vec (take 10 terrain))
;;=>
[:r :o :y :g :b :v :r :o :y :g]


;; The slightly tricky aspect of this problem is that if the robot is
;; currently on the desired color, it has to move forward to the next
;; occurrence of that color, rather than being "already done."
;;
;; What this means is that the first or current color of the terrain
;; doesn't matter and can be discarded, but we have to add it to the
;; count.
(defn how-far-to-move [color terrain]
  (->> terrain
       ;; Drop the first one:
       rest
       (take-while #(not (= color %)))
       count
       ;; Include the first one:
       inc))

(check
  (= (how-far-to-move :r terrain)
     6)
  (= (how-far-to-move :o terrain)
     1))

(defn run-program
  ([prog terrain]
   (run-program 0 prog terrain))
  ([dist [color & remaining-prog] terrain]
   (if-not color
     dist
     (let [n (how-far-to-move color terrain)]
       (recur (+ n dist)
              remaining-prog
              (drop n terrain))))))

(check
  (= (run-program (sym->kws 'roygbv) terrain)
     11)
  (= (run-program (sym->kws 'vbgyor) terrain)
     30)
  (= (run-program (sym->kws 'vvvvvv) terrain)
     35))

;; Once again, the current input is on the Desktop, but our helper
;; function still works:
(comment
  (def input
    (sym->kws (slurp-input)))
  (run-program input terrain))

;; Now for the variation: pick the "rearrangement" of the "program"
;; which gives the longest journey.  The input is over a thousand
;; elements long, so it will be prohibitively expensive to try and
;; explore all the different permutations, but the instructions imply
;; we should pick the "longest next path" each time. In other words,
;; you don't have to try every possible permutation, but rather choose
;; the available letters left to you that give the longest next
;; increment.
;;
;; So we can treat the robot's "program" simply as a bag of colors,
;; and we want to choose the available color which gives the longest
;; path length in the next increment.

(comment
  (frequencies input)
  ;;=> MY VALUES ONLY:
  {:g 217, :r 286, :o 168, :v 101, :b 245})

;; A helper function returns the best color and the distance the robot walks:
(defn- best-color-and-dist [color-freqs terrain]
  (->> color-freqs
       keys
       (map (juxt identity #(how-far-to-move % terrain)))
       (sort-by second)
       (remove (comp zero? second))
       last))

;; Once a color is picked, we want to be able to remove it. When a
;; count of the color frequency goes to zero, we remove that color
;; entirely.
(defn- remove-color [colors-freq color]
  (->> (update colors-freq color dec)
       (remove (comp zero? second))
       (into {})))

;; For example,
(comment
  (remove-color {:red 10, :o 1} :o)
  ;;=>
  {:red 10})

;; In every iteration, we pick the best color, its distance, and
;; determine the new distance and the new color frequencies.  We're done
;; when there are no more colors to choose from.
(defn optimizing-program
  ([prog terrain]
   (optimizing-program 0 (frequencies prog) terrain))
  ([dist color-freqs terrain]
   (if (empty? color-freqs)
     dist
     (let [[color this-dist] (best-color-and-dist color-freqs terrain)]
       (recur (+ dist this-dist)
              (remove-color color-freqs color)
              (drop this-dist terrain))))))

(check
  (is (= (optimizing-program (sym->kws 'vrvbvg) terrain)
         ;;=>
         33))
  (is (= (optimizing-program (sym->kws 'groovyyoyo) terrain)
         ;;=>
         55))
  (is (= (optimizing-program (sym->kws 'roygbvroygbvroygbv) terrain)
         ;;=>
         103)))

(comment
  (optimizing-program input terrain)
  ;;=> MY VALUES ONLY:
  6097)

;; * December 3

;; I like how these forest maps look like little roguelike game boards.

;; For my explorations, I'm going to organize my maps like this, for
;; readability in my editor:
(def trees1-str "
.##..
.##.#
.....
#.##.
..##.
")

;; To consume these,
(defn- read-trees [trees-str]
  (->> trees-str
       str/split-lines
       (remove empty?)
       vec))

(def trees1 (read-trees trees1-str))
trees1
;;=>
[".##.." ".##.#" "....." "#.##." "..##."]

;; A point is a row, column pair $(r, c)$, with $(0, 0)$ being the upper left.
;; For example, the upper square of ~trees1~ is:
(def sq1 [[0 1]
          [0 2]
          [1 1]
          [1 2]])

;; We define a helper to tell whether a point is a tree:
(defn- tree? [board point] (= \# (get-in board point)))

(tree? trees1 [0 1])
;;=>
true

(tree? trees1 [0 0])
;;=>
false

;; This lets us define a "tree square detector":
(defn- tree-square? [board sq]
  (every? (partial tree? board) sq))

(tree-square? trees1 [[0 1]
                      [0 2]
                      [1 1]
                      [1 2]])
;;=>
true

(tree-square? trees1 [[0 1]
                      [0 2]
                      [2 1]
                      [2 2]])
;;=>
false

;; We want to check all the squares in a given map.  First we need to
;; know the height and width:
(defn- dims [board]
  [(count board) (count (first board))])

(dims trees1)
;;=>
[5 5]

;; Getting all the squares is a simple (though not optimally
;; efficient) ~for~ comprehension:
(defn- all-squares [board]
  (let [[nr nc] (dims board)]
    (for [r0 (range (- nr 1))
          r1 (range (inc r0) nr)
          c0 (range (- nc 1))
          c1 (range (inc c0) nc)
          :when (= (- r1 r0)
                   (- c1 c0))]
      [[r0 c0]
       [r0 c1]
       [r1 c0]
       [r1 c1]])))

;; And `tree-square` gives us the ones we want:
(defn tree-squares [board]
  (->> board
       all-squares
       (filter (partial tree-square? board))))

;; Check a few of the test cases:

(defn read-tree-count [tree-str]
  (->> tree-str
       read-trees
       tree-squares
       count))

(check (= 2 (read-tree-count trees1-str))
       (= 1 (read-tree-count "
#...#
.....
.....
.....
#...#"))
       (= 30 (read-tree-count "
#####
#####
#####
#####
#####")))

;; Once again, 'input' was saved to the Desktop:
(comment
  (-> (slurp-input)
      read-trees
      tree-squares
      count)
  ;;=> MY INPUT ONLY:
  408)

;; Next: allow rotations.  Their notion of "square" looks a little
;; funny given how my browser renders the text, but sketching out a
;; few grids on paper reveals a simplifying assumption: that one can
;; take any given square previously found of length $l$, and "rotate"
;; it by $n$ steps, up to $l-1$.  "Rotation" here means that upper
;; left moves right, upper right moves down, lower left moves up,
;; lower right moves left.  One must then "multiply" the number of
;; squares by $l$ to get the resulting set of points to test:
(defn- squares-with-rotation [board]
  (let [[nr nc] (dims board)]
    (apply concat
           (for [r0 (range (- nr 1))
                 r1 (range (inc r0) nr)
                 c0 (range (- nc 1))
                 c1 (range (inc c0) nc)
                 :when (= (- r1 r0)
                          (- c1 c0))]
             (for [l (range (- c1 c0))]
               [[r0 (+ c0 l)]
                [(+ r0 l) c1]
                [(- r1 l) c0]
                [r1 (- c1 l)]])))))

(defn tree-squares-with-rotation [board]
  (->> board
       squares-with-rotation
       (filter (partial tree-square? board))))

;; Do some checks.  Update our parse+count function:
(defn read-tree-count' [tree-str]
  (->> tree-str
       read-trees
       tree-squares-with-rotation
       count))

(check (= 1 (read-tree-count' "
#...#
.....
.....
.....
#...#"))
       (= 1 (read-tree-count' "
....#..
.......
#......
.......
......#
.......
..#...."))
       (= 6 (read-tree-count' "
..#....
....#..
.#....#
...#...
#....#.
..#....
....#.."))
       (= 5 (read-tree-count' "
#.###
.##.#
##.##
.#.#.
.##.#"))
       (= 196 (read-tree-count' "
#######
#######
#######
#######
#######
#######
#######")))

(comment
  (read-tree-count' (slurp-input))
  ;;=>
  2529)
