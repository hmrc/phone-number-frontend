#!/usr/bin/env bash

echo "*************************"
echo "* Stopping all services *"
echo "*************************"
sm2 --stop-all

echo "************************************"
echo "* Starting authentication services *"
echo "************************************"
sm2 --start AUTH AUTH_LOGIN_API AUTH_LOGIN_STUB IDENTITY_VERIFICATION USER_DETAILS

echo "**********************************************************************"
echo "* Starting phone number verification and user notifications services *"
echo "**********************************************************************"
sm2 --start PHONE_NUMBER_VERIFICATION USER_NOTIFICATIONS --appendArgs '{
    "PHONE_NUMBER_VERIFICATION":[
        "-Dauditing.enabled=false"
    ],
    "USER_NOTIFICATIONS":[
        "-Dauditing.enabled=false"
    ]
}'

