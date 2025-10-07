(ns app.login-utils
  (:require [reagent.core :as r]))

(def mock-user-db-coll
  [{:user-id  "3e50c1de-06d8-4a26-8809-17060aa55e7d"
    :email-address    "ipsum@dolor.com"
    :username "ipsum"
    :password "dolor"}
   {:user-id  "3e50c1de-06d8-4a26-8809-17060aa55e7d"
    :email-address    "arifian.rahardianda@zeniuseducation.com"
    :username "ari"
    :password "fian"}
   {:user-id  "b15af7c5-932f-411a-b35d-b3b466de4c8d"
    :email-address    "asdf@asdf.com"
    :username "asdf"
    :password "asdf"}])

(defn check-nil-then-predicate
  "Check if the value is nil, then apply the predicate"
  [value predicate]
  (if (nil? value)
    false
    (predicate value)))

(defn valid-email?
  [email]
  (check-nil-then-predicate email (fn [arg] (boolean (first (re-seq #"\w+@\w+.\w+" arg))))))

(defn eight-or-more-characters?
  [word]
  (check-nil-then-predicate word (fn [arg] (> (count arg) 7))))

(defn has-special-character?
  [word]
  (check-nil-then-predicate word (fn [arg] (boolean (first (re-seq #"\W+" arg))))))

(defn has-number?
  [word]
  (check-nil-then-predicate word (fn [arg] (boolean (re-seq #"\d+" arg)))))

(defn prompt-message
  "A prompt that will animate to help the user with a given input"
  [message]
  [:div {:class "my-messages"}
   [:div {:class "prompt message-animation"} [:p message]]])

(defn input-element
  "An input element which updates its value on change"
  [id name type value]
  [:input {:id id
           :name name
           :class "form-control"
           :type type
           :required ""
           :value @value
           :on-change #(reset! value (-> % .-target .-value))}])

(defn username-input
  [username-atom]
  (input-element "uname" "uname" "text" username-atom))

(defn email-input
  [email-address-atom]
  (input-element "email" "email" "email" email-address-atom))

(defn pwd-input
  [pwd-atom]
  (input-element "pwd" "pwd" "password" pwd-atom))

(defn input-and-prompt
  "Creates an input box and a prompt box that appears above the input when the input comes into focus. Also throws in a little required message"
  [label-value input-name input-type input-element-arg prompt-element required?]
  (let [input-focus (atom false)]
    (fn []
      [:div
       [:label label-value]
       (if @input-focus prompt-element [:div])
       [input-element input-name input-name input-type input-element-arg input-focus]
       (if (and required? (= "" @input-element-arg))
         [:div "Field is required!"]
         [:div])])))

(defn email-form [email-address-atom]
  (input-and-prompt "email"
                    "email"
                    "email"
                    email-address-atom
                    (prompt-message "What's your email address?")
                    true))

(defn name-form [name-atom]
  (input-and-prompt "username"
                    "name"
                    "text"
                    name-atom
                    (prompt-message "What's your name?")
                    true))

(defn password-requirements
  "A list to describe which password requirements have been met so far"
  [password requirements]
  [:div
   [:ul (->> requirements
             (filter (fn [req] (not ((:check-fn req) @password))))
             (doall)
             (map (fn [req] ^{:key req} [:li (:message req)])))]])

(defn password-form
  [password]
  (let [password-type-atom (atom "password")]
    (fn []
      [:div
       [(input-and-prompt "password"
                          "password"
                          @password-type-atom
                          password
                          (prompt-message "What's your password")
                          true)]
       [password-requirements password [{:message "8 or more characters" :check-fn eight-or-more-characters?}
                                        {:message "At least one special character" :check-fn has-special-character?}
                                        {:message "At least one number" :check-fn has-number?}]]])))

(defn wrap-as-element-in-form
  [element]
  [:div {:class "row form-group"}
   element])

(defn username-login-api-mock [username password]
  (let [user (filter #(= username (:username %)) mock-user-db-coll)]
    (if-let [user-exist (first user)]
      (if-let [password-matched (= password (:password user-exist))]
        (-> user-exist (dissoc :password))
        nil)
      nil)))

(defn email-login-api-mock [email-address password]
  (let [user (filter #(= email-address (:email-address %)) mock-user-db-coll)]
    (if-let [user-exist (first user)]
      (if-let [password-matched (= password (:password user-exist))]
        (-> user-exist (dissoc :password))
        nil)
      nil)))
