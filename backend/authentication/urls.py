from django.urls import path
from . import views

urlpatterns = [
    path('login/', views.simple_login, name='simple-login'),
    path('register/', views.simple_register, name='simple-register'),
]