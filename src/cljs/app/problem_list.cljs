(ns app.problem-list
  (:require [app.data :as data]
            [app.state :as state :refer [db session site-db-solutions-mock db-problems]]
            [clojure.string :as str]
            [reagent.core :as r]))

(def user-data (r/cursor db [:solutions]))

(def sort-by-solved (r/cursor db [:sort-by-solved]))

(defn sorted-problems []
  (let [data-state (map #(assoc % :solution (get @user-data (:id %)))
                        data/problems)
        sorted (if (nil? @sort-by-solved)
                 (sort-by :id data-state)
                 (sort-by :solution #(not (nil? %)) data-state))]
    (if (false? @sort-by-solved) (reverse sorted) sorted)))

(defn get-problem-status [id]
  (let [{:keys [passed failed]}
        (get @user-data (js/parseInt id))
        progress (str passed "/" (+ passed failed))]
    (cond
      (and passed (zero? failed))
      [:span {:style {:color "green"}} (str progress " Passed!")]
      (not (nil? passed)) progress
      :else "-")))

(defn problem-list-item [{:keys [id title _tags difficulty]}]
  [:tr
   [:td id]
   [:td
    [:a {:href (state/href :problem/item {:id id})}
     title]]
   [:td difficulty]
   [:td (get-problem-status id)]])

;; (defn update-solution-data-mock [local-solution session-data db-solutions]
;;   (let [session-data (select-keys @session-data [:user-id :username])
;;         merged-session-data (merge @local-solution session-data)]
;;     (swap! db-solutions assoc (:user-id session-data) merged-session-data)))

(defn problem-list []
  [:<>
   [:h3 "Problems "
    [:small (str "(" (count data/problems) ")")]
    ;; [:button {:on-click #(update-solution-data-mock db session site-db-solutions-mock)
    ;;           :style {:margin-top "1rem"}}
    ;;  "Save"]
    ]
   (into [:table
          [:thead
           [:tr
            [:th {:on-click #(swap! sort-by-solved (fn [] nil))} "No."]
            [:th "Name"]
            [:th "Difficulty"]
            [:th
             {:on-click #(swap! sort-by-solved not)}
             (str "Status  " (case @sort-by-solved
                               true "🠕" false "🠗" nil ""))]]]
          [:tbody
           (for [problem (sorted-problems)]
             ^{:key (:id problem)}
             [problem-list-item problem])]])])

(defn view []
  [:div
   [problem-list]])

(comment
  @db-problems
  (reset! db-problems [])
  )
