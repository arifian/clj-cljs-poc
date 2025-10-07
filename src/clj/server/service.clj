(ns server.service
  (:require [io.pedestal.http :as http]
            [io.pedestal.http.route :as route]
            [io.pedestal.http.body-params :as body-params]
            [io.pedestal.http.ring-middlewares :as http-middlewares]
            [io.pedestal.test :as http-test]
            [db.mongo]
            [ring.util.response :as ring-resp]
            [wrench.core :as cfg]))

(cfg/def port
  {:name    :server/port
   :spec    int?
   :default 7999
   :require true})

(cfg/def env
  {:name    :server/env
   :spec    keyword?
   :default :dev
   :require true})

(defn about-page
  [request]
  (ring-resp/response (format "Clojure %s - served from %s"
                              (clojure-version)
                              (route/url-for ::about-page))))

(defn home-page
  [request]
  (ring-resp/response "Hello World!"))

(defn api-ipsum
  [request]
  (do (println "my-request " request)
      (ring-resp/response {:id 129387129387
                           :collection [#{}]})))

(defn response [status body & {:as headers}]
  {:status status :body body :headers headers})

(def ok (partial response 200))

(def echo
  {:name :echo
   :enter
   (fn [context]
     (let [request (:request context)
           ;; ppp (println (keys request))
           ;; pp (select-keys request [:query-string :path-params :body :content-type :edn-params])
           ;; p (println "print request " pp)
           edn-params (:edn-params request)
           res {:status 200 :body {:id 129387129387
                                   :text "this is echo"
                                   :collection [#{"asdf" 123 "asdkjh"}]}}
           ;; (ok context)
           ]
       (assoc context :response res)))})

(def get-problems
  {:name :get-problems
   :enter
   (fn [context]
     (let [request (:request context)
           res     {:status 200 :body ["hellow from get-problems"]}]
       (assoc context :db-conn db.mongo/db-conn)))
   :leave
   (fn [context]
     (let [request (:request context)
           body    (db.mongo/get-all-problems (:db-conn context))
           ;; p (println "body-type" (type body))
           res     {:status 200 :body body}]
       (assoc context :response res)))})

;; Defines "/" and "/about" routes with their associated :get handlers.
;; The interceptors defined after the verb map (e.g., {:get home-page}
;; apply to / and its children (/about).
(def common-interceptors [(body-params/body-params) http/html-body ;; (http-middlewares/multipart-params)
                          ])

;; Tabular routes
(def routes #{["/" :get (conj common-interceptors `home-page)]
              ["/about" :get (conj common-interceptors `about-page)]
              ["/api/problems" :get (conj common-interceptors get-problems) :route-name :api-get-problems]
              ["/api/ipsum" :post (conj common-interceptors echo) :route-name :ipsum-create]
              ["/api/ipsum" :get (conj common-interceptors echo) :route-name :ipsum-query-form]
              ;; ["/api/ipsum/:ipsum-id" :get (conj common-interceptors echo) :route-name :ipsum-view]
              ;; ["/api/ipsum/:ipsum-id" :post (conj common-interceptors echo) :route-name :ipsum-item-create]
              ;; ["/api/ipsum/:ipsum-id/:item-id" :get (conj common-interceptors echo) :route-name :ipsum-item-view]
              ;; ["/api/ipsum/:ipsum-id/:item-id" :put (conj common-interceptors echo) :route-name :ipsum-item-update]
              ;; ["/api/ipsum/:ipsum-id/:item-id" :delete (conj common-interceptors echo) :route-name :ipsum-item-delete]
              })

;; Map-based routes
;(def routes `{"/" {:interceptors [(body-params/body-params) http/html-body]
;                   :get home-page
;                   "/about" {:get about-page}}})

;; Terse/Vector-based routes
;(def routes
;  `[[["/" {:get home-page}
;      ^:interceptors [(body-params/body-params) http/html-body]
;      ["/about" {:get about-page}]]]])



;; Consumed by the-next-big-server-side-thing.server/create-server
;; See http/default-interceptors for additional options you can configure
(def service {:env env
              ;; You can bring your own non-default interceptors. Make
              ;; sure you include routing and set it up right for
              ;; dev-mode. If you do, many other keys for configuring
              ;; default interceptors will be ignored.
              ;; ::http/interceptors []
              ::http/routes routes

              ;; Uncomment next line to enable CORS support, add
              ;; string(s) specifying scheme, host and port for
              ;; allowed source(s):
              ;;
              ;; "http://localhost:8080"
              ;;
              ::http/allowed-origins ["http://localhost:7999" "http://localhost:8000" "*"]

              ;; Tune the Secure Headers
              ;; and specifically the Content Security Policy appropriate to your service/application
              ;; For more information, see: https://content-security-policy.com/
              ;;   See also: https://github.com/pedestal/pedestal/issues/499
              ;;::http/secure-headers {:content-security-policy-settings {:object-src "'none'"
              ;;                                                          :script-src "'unsafe-inline' 'unsafe-eval' 'strict-dynamic' https: http:"
              ;;                                                          :frame-ancestors "'none'"}}

              ;; Root for resource interceptor that is available by default.
              ::http/resource-path "/public"

              ;; Either :jetty, :immutant or :tomcat (see comments in project.clj)
              ;;  This can also be your own chain provider/server-fn -- http://pedestal.io/reference/architecture-overview#_chain_provider
              ::http/type :jetty
              ;;::http/host "localhost"
              ::http/port port
              ;; Options to pass to the container (Jetty)
              ::http/container-options {:h2c? true
                                        :h2? false
                                        ;:keystore "test/hp/keystore.jks"
                                        ;:key-password "password"
                                        ;:ssl-port 8443
                                        :ssl? false
                                        ;; Alternatively, You can specify you're own Jetty HTTPConfiguration
                                        ;; via the `:io.pedestal.http.jetty/http-configuration` container option.
                                        ;:io.pedestal.http.jetty/http-configuration (org.eclipse.jetty.server.HttpConfiguration.)
                                        }})
