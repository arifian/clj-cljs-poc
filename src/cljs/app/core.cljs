(ns app.core
  (:require [app.routes :as routes]
            [app.login :as login]
            [reagent.dom :as rdom]
            [reagent.core :as r]
            [app.ajax :as ajx]
            [app.state :as state :refer [db session site-db-solutions-mock]]))

(def notification
  [:div {:style {:background-color "#D6D0FD"
                 :position         "absolute"
                 :top              0
                 :left             0
                 :width            "100%"
                 :text-align       "center"
                 :padding          "0.5rem"}}
   [:small
    "Ipsum Notification!"]])

(defn header []
  [:header
   [:h1 "progen-dojo"]
   [:p
    [:small
     [:a {:href (state/href :home)} "home"]
     " | "
     [:a {:on-click #(ajx/get-problems)
          :href (state/href :problem/list)} "problems"]
     " | "
     [:a {:href (state/href :ranking/user)} "ranking"]
     " | "
     [:a {:on-click #(login/logout-api-mock)
          :href (state/href :login)} "logout"]
     " | "
     [:a (str (:username @session))]]]
   notification])

(defn main []
  [:div
   [header]
   (when-let [match @routes/match]
     (let [view (:view (:data match))]
       [view match]))])
 
(defn ^:dev/after-load mount []
  (rdom/render
   [main]
   (js/document.getElementById "app")))

(defn init! []
  (routes/init!)
  (mount))

(init!)

(comment
  (defn reset-local []
    (for [local [db session site-db-solutions-mock]]
      (reset! local {})))
  
  ;; also clear db on logout
  ;; init data from db-solutions on login

  (update-solution-data-mock db session site-db-solutions-mock)

  (merge @db @session)
  
  (swap! site-db-solutions-mock assoc :uid (merge @db @session))
  @db
  @session
  @site-db-solutions-mock
  (reset-local)
  
  (update-in [{}])
  )
