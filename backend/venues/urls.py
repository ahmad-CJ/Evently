# from django.urls import path
# from . import views

# urlpatterns = [
#     path('', views.VenueListCreateView.as_view(), name='venue-list-create'),
#     path('<int:pk>/', views.VenueDetailView.as_view(), name='venue-detail'),
#     path('search/', views.VenueSearchView.as_view(), name='venue-search'),
# ]

from django.urls import path
from . import views

urlpatterns = [
    path('', views.VenueListCreateView.as_view(), name='venue-list'),
    path('<int:pk>/', views.VenueDetailView.as_view(), name='venue-detail'),  # أضف هذا
]