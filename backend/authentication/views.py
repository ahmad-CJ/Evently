from rest_framework import status
from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework.permissions import AllowAny, IsAuthenticated
from django.contrib.auth import authenticate
from users.models import User

@api_view(['POST'])
@permission_classes([AllowAny])
def simple_login(request):
    """تسجيل دخول مبسط للتطوير"""
    username = request.data.get('username')
    password = request.data.get('password')
    
    try:
        user = User.objects.get(username=username)
        if user.check_password(password):
            return Response({
                'success': True,
                'user': {
                    'id': user.id,
                    'username': user.username,
                    'email': user.email,
                    'user_type': user.user_type
                }
            })
        else:
            return Response({
                'success': False,
                'error': 'كلمة المرور غير صحيحة'
            }, status=status.HTTP_400_BAD_REQUEST)
    except User.DoesNotExist:
        return Response({
            'success': False,
            'error': 'المستخدم غير موجود'
        }, status=status.HTTP_400_BAD_REQUEST)

@api_view(['POST'])
@permission_classes([AllowAny])
def simple_register(request):
    """تسجيل مستخدم جديد مبسط"""
    username = request.data.get('username')
    password = request.data.get('password')
    email = request.data.get('email')
    user_type = request.data.get('user_type', 'customer')
    
    if User.objects.filter(username=username).exists():
        return Response({
            'success': False,
            'error': 'اسم المستخدم موجود مسبقاً'
        }, status=status.HTTP_400_BAD_REQUEST)
    
    try:
        user = User.objects.create_user(
            username=username,
            password=password,
            email=email,
            user_type=user_type
        )
        
        return Response({
            'success': True,
            'user': {
                'id': user.id,
                'username': user.username,
                'email': user.email,
                'user_type': user.user_type
            }
        })
    except Exception as e:
        return Response({
            'success': False,
            'error': str(e)
        }, status=status.HTTP_400_BAD_REQUEST)