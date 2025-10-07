(ns app.home
  (:require [app.data :as data]
            [app.state :as state :refer [db]]
            [reagent.core :as r]))

(defn view []
  [:div
   [:p
    "Also keeping 4clojure alive forever! This site uses same framework from "
    [:a {:href "https://github.com/oxalorg/4ever-clojure"}
     "github.com/oxalorg/4ever-clojure"]]
   [:p
    "Please note that codes are evaluated completely in the browser. So
    not all Java interop works, but some of it is the same in JS if you're
    lucky. Check "
    [:a {:href "https://cljs.info/cheatsheet/"} "cljs-cheatsheet"]
    " for more info!"]])
