(ns app.routes
  (:require [app.home :as home]
            [app.login :as login]
            [app.ranking :as ranking]
            [app.problem :as problem]
            [app.problem-list :as plist]
            [app.solution :as solution]
            [reagent.core :as r]
            [reitit.frontend :as rf]
            [reitit.frontend.controllers :as rfc]
            [reitit.frontend.easy :as rfe]))

(defonce match (r/atom nil))

(def routes
  [["/" {:name :login
         :view login/view}]
   ["/home" {:name :home
             :view home/view}]
   ["/problem" {:name :problem/list
                :view plist/view}]
   ["/ranking/user" {:name :ranking/user
                     :view ranking/view}]
   ["/problem/:id" {:name :problem/item
                    :view problem/view}]
   ["/problem/:id/solutions" {:name        :solution/list
                              :view        solution/list-view
                              :controllers [{:parameters {:path [:id]}
                                             :start      (fn [{:keys [path]}]
                                                           (solution/state-init! (:id path)))}]}]])

(defn route-handler [new-match]
  (swap! match
         (fn [old-match]
           (when new-match
             (assoc new-match
                    :controllers (rfc/apply-controllers (:controllers old-match) new-match))))))

(defn init! []
  (rfe/start!
   (rf/router routes)
   route-handler
   {:use-fragment true}))
