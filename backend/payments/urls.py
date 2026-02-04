from django.urls import path
from . import views

urlpatterns = [
    path('booking/<int:booking_id>/create/', views.create_payment, name='create-payment'),
    path('booking/<int:booking_id>/status/', views.payment_status, name='payment-status'),
    path('webhook/', views.payment_webhook, name='payment-webhook'),
]
