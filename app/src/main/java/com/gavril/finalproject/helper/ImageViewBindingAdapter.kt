package com.gavril.finalproject.helper

import android.util.Log
import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide

object ImageViewBindingAdapter {
    @JvmStatic
    @BindingAdapter("urlImage")
    fun ImageView.loadUrlString(urlImage: String?){
        var finalUrl = urlImage ?: return

        Log.d("IMAGE_URL", finalUrl)

        if (finalUrl.contains("drive.google.com/file/d/")) {
            val fileId = finalUrl.substringAfter("/d/").substringBefore("/")
            finalUrl = "https://drive.google.com/uc?export=view&id=$fileId"
        }
        Glide.with(context)
            .load(finalUrl)
            .into(this)
        /*Log.d("IMG_CHECK", "URL = $urlImage")
        setImageBitmap(null)
        urlImage?.let{ value ->
            Glide.with(context)
                .load(value)
                .into(this)
        }*/
    }
}