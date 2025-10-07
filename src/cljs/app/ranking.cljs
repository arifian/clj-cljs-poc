(ns app.ranking
  (:require [reagent.core :as r]
            [app.state :as state :refer [db site-db-solutions-mock]]))

(defn get-users-sort-by-solution-count [data]
  (->> (vals @site-db-solutions-mock)
       (map-indexed (fn [idx itm]
                      (assoc (update-in itm [:solutions] count)
                             :order (inc idx))))
       (sort-by (juxt :solutions :username) >)))

(defn user-ranking-list-item [{:keys [order username solutions]}]
  [:tr
   [:td order]
   [:td username]
   [:td solutions]])

(defn ranking []
  [:<>
   [:h3 "User Ranking "
    [:small (str "(" (count @site-db-solutions-mock) ")")]]
   (into [:table
          [:thead
           [:tr
            [:th ;; {:on-click #(swap! sort-by-solved (fn [] nil))}
             "No."]
            [:th "Name"]
            [:th "Solved"]
            ;; [:th
            ;;  {:on-click #(swap! sort-by-solved not)}
            ;;  (str "Status  " (case @sort-by-solved
            ;;                    true "🠕" false "🠗" nil ""))]
            ]]
          [:tbody
           (for [user (get-users-sort-by-solution-count @site-db-solutions-mock)]
             ^{:key (:user-id user)}
             [user-ranking-list-item user])
           ]])])

(defn view []
  [:div
   [ranking]])

(comment
  (get-users-sort-by-solution-count @site-db-solutions-mock)
  
  (->> (vals @site-db-solutions-mock)
       (map #(update-in % [:solutions] count))
       (sort-by :solutions))
  
  (count @site-db-solutions-mock)
  )
