#!/usr/bin/env bash

sm2 --start PHONE_NUMBER_VERIFICATION USER_NOTIFICATIONS --appendArgs '{
    "PHONE_NUMBER_VERIFICATION":[
        "-Dauditing.enabled=false"
    ],
    "USER_NOTIFICATIONS":[
        "-Dauditing.enabled=false"
    ]
}'

