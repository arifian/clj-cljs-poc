(ns config
  (:require [wrench.core :as cfg]
            [mount.core :as mount]))

;; (cfg/reset! :env (cfg/from-file "config.edn"))

;; (cfg/validate-and-print)

(mount/defstate http-config
  :start (do (println "Loading Config...")
             (cfg/reset! :env (cfg/from-file "config.edn"))
             (if (cfg/validate-and-print)
               (cfg/config)
               (do (println "Unable to start, because config is not correct")
                   (System/exit 1))))
  :stop (do (println "Unloading Config...")
            (cfg/reset! :env {})
            (cfg/config)))
