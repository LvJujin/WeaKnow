package me.ljj.weaknow.domain.response

data class AMapSearchResponse(
    val status: String,
    val info: String,
    val infocode: String,
    val count: String,
    val suggestion: Suggestion,
    val pois: List<Poi> = emptyList()
)

data class Suggestion(
    val keywords: List<String> = emptyList(),
    val cities: List<City> = emptyList()
)

data class City(
    val name: String,
    val num: List<String>,
    val citycode: String,
    val adcode: String
)

data class Poi(
    val parent: List<String>,
    val distance: List<String>,
    val keytag: String,
    val importance: List<String>,
    val bizExt: BizExt,
    val type: String,
    val photos: List<Photo>,
    val building: List<String>,
    val typecode: String,
    val shopinfo: String,
    val poiweight: List<String>,
    val adname: String,
    val featuredReviewsRemake: List<String>,
    val tel: List<String>,
    val id: String,
    val address: String,
    val spaceNum: List<String>,
    val pname: String,
    val bizType: List<String>,
    val cityname: String,
    val childtype: List<String>,
    val atag: List<String>,
    val name: String,
    val location: String,
    val shopid: List<String>,
    val favoriteNum: List<String>,
    val featuredReviews: List<String>
)

data class BizExt(
    val cost: List<String>,
    val rating: List<String>
)

data class Photo(
    val title: List<String>,
    val url: String
)