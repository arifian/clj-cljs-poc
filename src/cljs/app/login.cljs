(ns app.login
  (:require [reagent.core :as r]
            [app.login-utils :as lu]
            [app.state :as state :refer [db session site-db-solutions-mock]]))

(defn logout-api-mock []
  (do (reset! session {})
      (reset! db {})))

;; (defn login-form []
;;   (let [username (r/atom "")
;;         password (r/atom "")]
;;     (fn []
;;       [:div.form {:action "/home" :method "get"}
;;        [:label {:for "uname"} "username"]
;;        [lu/username-input username]
;;        [:label {:for "pwd"} "password"]
;;        [lu/pwd-input password] [:br]
;;        [:input {:on-click #(do (reset! session (lu/login-api-mock @username @password))
;;                                (if @session
;;                                  (println @session)
;;                                  nil))
;;                 :type "submit"
;;                 :value "login"}]])))

;; (swap! user-data assoc (:id problem) {:code   user-solution
;;                                       :passed passed
;;                                       :failed failed})

(defn login-form-2 []
  (let [email-address (r/atom nil)
        ;; username (r/atom nil)
        password (r/atom nil)]
    (fn []
      [:div {:class "signup-wrapper"}
       [:form {:action (if @session (state/href :home) nil) :method "post"}
        (lu/wrap-as-element-in-form [lu/email-form email-address])
        ;; (lu/wrap-as-element-in-form [lu/name-form username])
        (lu/wrap-as-element-in-form [lu/password-form password])
        [:input {:on-click #(if-let [session-res (swap! session merge (lu/email-login-api-mock @email-address @password))]
                              (if session-res
                                (swap! db merge (select-keys (get @site-db-solutions-mock (:user-id @session) {}) [:solutions]))
                                nil)
                              nil)
                 :type     "submit"
                 :value    "login"}]]])))

(defn view []
  [:div
   [login-form-2]])

(comment
  @session
  )

;; <form action="/action_page.php" method="get">
;; <label for="fname">First name:</label>
;; <input type="text" id="fname" name="fname"><br><br>

;; <label for="lname">Last name:</label>
;; <input type="text" id="lname" name="lname"><br><br>
;; <input type="submit" value="Submit">
;; </form>
