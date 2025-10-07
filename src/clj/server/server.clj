(ns server.server
  ;; (:gen-class) ; for -main method in uberjar
  (:require [io.pedestal.http :as http]
            [io.pedestal.http.route :as route]
            [server.service :as service]
            [mount.core :as mount]
            [db.mongo :as mdb]))

;; This is an adapted service map, that can be started and stopped
;; From the REPL you can call http/start and http/stop on this service
(defonce runnable-service (http/create-server service/service))

(defn run-dev
  "The entry-point for 'lein run-dev'"
  [& args]
  (println "\nCreating your"service/env"server...")
  (-> service/service ;; start with production configuration
      (merge {:env                   service/env
              ;; do not block thread that starts web server
              ::http/join?           false
              ;; Routes can be a function that resolve routes,
              ;;  we can use this to set the routes to be reloadable
              ::http/routes          #(route/expand-routes (deref #'service/routes))
              ;; all origins are allowed in dev mode
              ::http/allowed-origins {:creds true :allowed-origins (constantly true)}
              ;; Content Security Policy (CSP) is mostly turned off in dev mode
              ::http/secure-headers  {:content-security-policy-settings {:object-src "'none'"}}})
      ;; Wire up interceptor chains
      http/default-interceptors
      http/dev-interceptors
      http/create-server
      http/start))

(mount/defstate http-server-mount
  :start (case service/env
           :dev (run-dev)
           :prod (run-dev) ;; update on prod req
           (run-dev))
  :stop (http/stop http-server-mount))

;; If you package the service up as a WAR,
;; some form of the following function sections is required (for io.pedestal.servlet.ClojureVarServlet).

;;(defonce servlet  (atom nil))
;;
;;(defn servlet-init
;;  [_ config]
;;  ;; Initialize your app here.
;;  (reset! servlet  (http/servlet-init service/service nil)))
;;
;;(defn servlet-service
;;  [_ request response]
;;  (http/servlet-service @servlet request response))
;;
;;(defn servlet-destroy
;;  [_]
;;  (http/servlet-destroy @servlet)
;;  (reset! servlet nil))

